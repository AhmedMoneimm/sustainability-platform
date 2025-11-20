import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Asset } from '../../models/asset.model';

@Component({
  selector: 'app-asset-modal',
  templateUrl: './asset-modal.component.html',
  styleUrls: ['./asset-modal.component.scss']
})
export class AssetModalComponent implements OnInit {
  @Input() asset: Asset | null = null;
  @Output() save = new EventEmitter<Partial<Asset>>();
  @Output() close = new EventEmitter<void>();

  assetForm: FormGroup;

  constructor(private formBuilder: FormBuilder) {
    this.assetForm = this.formBuilder.group({
      name: ['', [Validators.required, Validators.minLength(3)]],
      region: ['', [Validators.required]],
      energyTarget: ['', [Validators.required, Validators.min(0)]],
      status: ['ACTIVE', [Validators.required]]
    });
  }

  ngOnInit(): void {
    if (this.asset) {
      this.assetForm.patchValue({
        name: this.asset.name,
        region: this.asset.region,
        energyTarget: this.asset.energyTarget,
        status: this.asset.status
      });
    }
  }

  onSubmit(): void {
    if (this.assetForm.valid) {
      this.save.emit(this.assetForm.value);
    }
  }

  onClose(): void {
    this.close.emit();
  }
}

